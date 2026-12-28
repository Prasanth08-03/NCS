
import { Component, ErrorHandler, HostListener, OnInit } from '@angular/core';
import { DialogService } from '../../shared/services/dialog-service';
import { NotificationService } from '../../shared/services/notification-service';
import { VideoService } from '../../shared/services/video-service';
import { UtilityService } from '../../shared/services/utility-service';
import { MediaService } from '../../shared/services/media-service';
import { ErrorHandlerService } from '../../shared/services/error-handler-service';


@Component({
  selector: 'app-video-list',
  standalone: false,
  templateUrl: './video-list.html',
  styleUrl: './video-list.css',
})
export class VideoList implements OnInit {
  pagedVideo: any = [];
  loading = false;
  loadingMore = false;
  searchQuery = '';

  pageSize = 10;
  currentPage = 0;
  totalPages = 0;
  totalElements = 0;
  hasMoreVideo = true;


  totalVideos = 0;
  publishedVideos = 0;
  totalDurationSeconds = 0;

  //data = new MatTableDataSource<any>([]);


  constructor(private dialogService: DialogService,
    private notification: NotificationService,
    private videoService: VideoService,
    public utilityService: UtilityService,
    public mediaService: MediaService,
    private errorHandlerService: ErrorHandlerService

  ) { }

  ngOnInit(): void {
    this.load();
    this.loadStats();
  }

  @HostListener('window:scroll')
  onScroll(): void {
    const scrollPosition = window.pageXOffset + window.innerHeight;
    const pageHeight = document.documentElement.scrollHeight;

    if (scrollPosition >= pageHeight - 200 && !this.loadingMore && !this.loading && this.hasMoreVideo) {
      this.loadMoreVideos();
    }
  }

  load() {
    this.loading = true;
    this.currentPage = 0;
    this.pagedVideo = [];
    const search = this.searchQuery.trim() || undefined;

    this.videoService.getAllAdminVideos(this.currentPage, this.pageSize, search).subscribe({
      next: (response: any) => {
        this.pagedVideo = response.content;
        this.totalElements = response.totalElements;
        this.totalPages = response.totalPages;
        this.currentPage = response.number;
        this.hasMoreVideo = this.currentPage < this.totalPages - 1;
        //this.data.data =this.pagedVideo,
        this.loading = false;
      },
      error: (err) => {
        this.loadingMore = false;
        this.errorHandlerService.handle(err, 'Failed to  load more videos');
      }

    });

  }

  loadMoreVideos() {
    if (this.loadingMore || !this.hasMoreVideo) return;

    this.loadingMore = true;
    const nextPage = this.currentPage + 1;
    const search = this.searchQuery.trim() || undefined;

    this.videoService.getAllAdminVideos(nextPage, this.pageSize, search).subscribe({
      next: (response: any) => {
        this.pagedVideo = [...this.pagedVideo, ...response.content];
        this.currentPage = response.number;
        this.hasMoreVideo = this.currentPage < this.totalPages - 1;
        this.loadingMore = false;
      },
      error: (err) => {
        this.loadingMore = false;
        this.errorHandlerService.handle(err, 'Failed to  load more videos');
      }

    })
  }

  loadStats() {
    this.videoService.getStatsByAdmin().subscribe((stats: any) => {
      this.totalVideos = stats.totalVideos;
      this.publishedVideos = stats.publishedVideos;
      this.totalDurationSeconds = stats.totalDurationSeconds;
    })
  }

  onSearchChange(event: Event) {
    const input = event.target as HTMLInputElement;
    this.searchQuery = input.value;
    this.currentPage = 0;
    this.load();
  }
  play(video: any) {
    this.dialogService.openVideoPlayer(video);
  }


  createNew() {
    const dialogRef = this.dialogService.openVideoFromDialog('create');
    dialogRef.afterClosed().subscribe(response => {

      if (response) {
        this.load();
        this.loadStats();
      }
    })

  }

  edit(video: any) {
    const dialogRef = this.dialogService.openVideoFromDialog('edit', video);
    dialogRef.afterClosed().subscribe(response => {

      if (response) {
        this.load();
        this.loadStats();
      }
    })
  }

  remove(video: any) {
    this.dialogService.openConfirmation(
      'Delete Video?',
      `Are u sure u want to delete the video"${video.title}"? This action cannot be undone`,
      'Delete',
      'Cancel',
      'danger'
    ).subscribe(response => {
      if (response) {
        this.loading = true;
        this.videoService.deleteVideoByAdmin(video.id).subscribe({
          next: () => {
            this.notification.success('video deleted successfully');
            this.load();
            this.loadStats();
          },
          error: (err) => {
            this.loadingMore = false;
            this.errorHandlerService.handle(err, 'Failed to delete videos.Please try again');
          }
        })
      }
    });
  }

  togglePublish(event: any, video: any) {
    const newPublishedState = event.checked;

    this.videoService.setPublishedByAdmin(video.id, newPublishedState).subscribe({
      next: (response) => {
        video.published = newPublishedState;
        this.notification.success(`Video ${video.published ? 'published' : 'unpublished'} successfully`);
        this.loadStats();
      },
      error: (err) => {
        video.published = !newPublishedState;
        this.errorHandlerService.handle(err, 'Failed to update the status.Please try again');
      }
    });
  }

  getPublishedCount():number{
    return this.publishedVideos;
  }

  getTotalDuration():string{
    const total =this.totalDurationSeconds;
    const hours = Math.floor(total / 3600);
    const minutes =Math.floor((total % 3600)/60);

    if(hours >0){
        return `${hours}h ${minutes}m`;
    }
    return `${minutes}m`
  }

  formatDuration(seconds :number):string{
     return this.utilityService.formDuration(seconds);
  }

  getPosterUrl(video:any){
    return this.mediaService.getMediaUrl(video.poster,'image',{
      useCache:true
    });
  }

  clearSearch(){

  }
}
